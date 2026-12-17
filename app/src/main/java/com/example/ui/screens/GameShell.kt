package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ArcadiaStrings
import com.example.model.AppLanguage
import com.example.model.GameId
import com.example.model.GameSessionResult
import com.example.ui.components.ArcadiaBackground
import com.example.ui.theme.LocalArcadiaPalette

@Composable
fun ArcadiaSplashOverlay(
    visible: Boolean,
    lang: AppLanguage
) {
    val palette = LocalArcadiaPalette.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        ArcadiaBackground {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arcadia_logo),
                    contentDescription = "Arcadia Logo",
                    modifier = Modifier
                        .size(120.dp)
                        .shadow(24.dp, RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = ArcadiaStrings.appTitle(lang),
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ArcadiaStrings.appSubtitle(lang),
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun GameScaffold(
    gameId: GameId,
    lang: AppLanguage,
    score: Int,
    bestScore: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalArcadiaPalette.current

    ArcadiaBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.surface)
                        .border(1.dp, palette.border, CircleShape)
                        .testTag("game_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ArcadiaStrings.gameTitle(gameId, lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (lang == AppLanguage.AR) "النقاط: $score  •  الأفضل: ${maxOf(score, bestScore)}"
                        else "Score: $score  •  Best: ${maxOf(score, bestScore)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surface)
                            .border(1.dp, palette.border, CircleShape)
                            .testTag("game_sound_btn")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Sound",
                            tint = palette.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surface)
                            .border(1.dp, palette.border, CircleShape)
                            .testTag("game_restart_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Restart",
                            tint = palette.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                content = content
            )
        }
    }
}

@Composable
fun GameResultOverlay(
    result: GameSessionResult,
    lang: AppLanguage,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val palette = LocalArcadiaPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = scaleIn() + fadeIn()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(result.gameId.gradientStart, result.gameId.gradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (result.won) Icons.Rounded.EmojiEvents else Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = if (result.won) {
                        if (lang == AppLanguage.AR) "أحسنت! فوز رائع" else "Awesome Win!"
                    } else {
                        if (lang == AppLanguage.AR) "انتهت الجولة!" else "Round Complete!"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                if (result.isNewRecord && result.score > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.coinGold.copy(alpha = 0.22f))
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR) "★ رقم قياسي جديد!" else "★ New High Score!",
                            color = palette.coinGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surfaceAlt)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResultStat(
                        label = if (lang == AppLanguage.AR) "النتيجة" else "Score",
                        value = result.score.toString(),
                        color = palette.textPrimary
                    )
                    ResultStat(
                        label = if (lang == AppLanguage.AR) "الأفضل" else "Best",
                        value = result.bestScore.toString(),
                        color = palette.accent
                    )
                    ResultStat(
                        label = if (lang == AppLanguage.AR) "عملات" else "Coins",
                        value = "+${result.coinsEarned + result.dailyBonusCoins}",
                        color = palette.coinGold
                    )
                }

                if (result.dailyChallengeCompletedNow) {
                    Text(
                        text = if (lang == AppLanguage.AR) {
                            "🎉 أكملت التحدي اليومي! (+${result.dailyBonusCoins} عملة)"
                        } else {
                            "🎉 Daily Challenge Complete! (+${result.dailyBonusCoins} coins)"
                        },
                        color = Color(0xFF1AD66D),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center
                    )
                }

                if (result.newlyUnlockedAchievements.isNotEmpty()) {
                    val names = result.newlyUnlockedAchievements.joinToString(" • ") {
                        ArcadiaStrings.achievementTitle(it, lang)
                    }
                    Text(
                        text = if (lang == AppLanguage.AR) "🏅 شارة جديدة: $names" else "🏅 Unlocked: $names",
                        color = palette.coinGold,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_home_btn"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (lang == AppLanguage.AR) "الرئيسية" else "Home")
                    }
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_replay_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                    ) {
                        Text(
                            text = if (lang == AppLanguage.AR) "أعد اللعب" else "Play Again",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStat(label: String, value: String, color: Color) {
    val palette = LocalArcadiaPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
    }
}
