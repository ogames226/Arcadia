package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArcadiaStrings
import com.example.model.AppLanguage
import com.example.model.AppThemeId
import com.example.model.ArcadiaState
import com.example.ui.components.CoinPill
import com.example.ui.theme.LocalArcadiaPalette
import com.example.ui.theme.paletteForTheme

@Composable
fun SettingsScreen(
    state: ArcadiaState,
    onUnlockOrSelectTheme: (AppThemeId) -> Boolean,
    onSoundToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val lang = state.language
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var shopMessage by remember { mutableStateOf<String?>(null) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    text = if (lang == AppLanguage.AR) "تصفير جميع البيانات؟" else "Reset all data?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (lang == AppLanguage.AR) {
                        "سيتم حذف جميع النقاط والأرقام القياسية والإنجازات والعملات وإعادة التطبيق لحالته الأولى."
                    } else {
                        "This will clear all high scores, achievements, coins, and reset the app to default."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    modifier = Modifier.testTag("confirm_reset_btn")
                ) {
                    Text(if (lang == AppLanguage.AR) "نعم، تصفير" else "Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(if (lang == AppLanguage.AR) "إلغاء" else "Cancel")
                }
            }
        )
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
                Text(
                    text = ArcadiaStrings.navSettings(lang),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
                CoinPill(coins = state.coins, onClick = {})
            }
        }

        // Theme & Coin Shop Section
        item {
            SectionCard(
                title = if (lang == AppLanguage.AR) "الثيمات والخلفيات (تُفتح بالعملات)" else "Themes & Backgrounds"
            ) {
                shopMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = palette.accent,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppThemeId.entries.chunked(2).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowThemes.forEach { themeId ->
                                val preview = paletteForTheme(themeId)
                                val isUnlocked = themeId in state.unlockedThemes
                                val isSelected = state.selectedTheme == themeId

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(palette.surfaceAlt)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) palette.accent else palette.border,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            val ok = onUnlockOrSelectTheme(themeId)
                                            shopMessage = if (!ok) {
                                                if (lang == AppLanguage.AR) {
                                                    "تحتاج ${themeId.priceCoins} عملة لفتح هذا الثيم!"
                                                } else {
                                                    "Need ${themeId.priceCoins} coins to unlock!"
                                                }
                                            } else null
                                        }
                                        .padding(12.dp)
                                        .testTag("theme_${themeId.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(preview.bgTop, preview.accent))
                                            )
                                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ArcadiaStrings.themeTitle(themeId, lang),
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                            color = palette.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = when {
                                                isSelected -> if (lang == AppLanguage.AR) "مُفعّل ✓" else "Active ✓"
                                                isUnlocked -> if (lang == AppLanguage.AR) "مفتوح" else "Unlocked"
                                                else -> "${themeId.priceCoins} 🪙"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUnlocked) palette.accent else palette.coinGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Audio, Haptics, Language
        item {
            SectionCard(title = if (lang == AppLanguage.AR) "التفضيلات" else "Preferences") {
                SettingToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = if (lang == AppLanguage.AR) "المؤثرات الصوتية" else "Sound Effects",
                    checked = state.soundEnabled,
                    onCheckedChange = onSoundToggle,
                    tag = "toggle_sound"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                SettingToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = if (lang == AppLanguage.AR) "الاهتزاز اللمسي" else "Haptic Vibration",
                    checked = state.vibrationEnabled,
                    onCheckedChange = onVibrationToggle,
                    tag = "toggle_vibration"
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = palette.accent
                        )
                        Text(
                            text = if (lang == AppLanguage.AR) "اللغة" else "Language",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageChip(
                            label = "العربية",
                            selected = lang == AppLanguage.AR,
                            onClick = { onLanguageChange(AppLanguage.AR) },
                            tag = "lang_ar"
                        )
                        LanguageChip(
                            label = "English",
                            selected = lang == AppLanguage.EN,
                            onClick = { onLanguageChange(AppLanguage.EN) },
                            tag = "lang_en"
                        )
                    }
                }
            }
        }

        // Share & Reset
        item {
            SectionCard(title = if (lang == AppLanguage.AR) "المشاركة والبيانات" else "Share & Data") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceAlt)
                        .clickable {
                            val shareText = if (lang == AppLanguage.AR) {
                                "جرّب تطبيق أركاديا (Arcadia) — صندوق 12 لعبة ممتعة تعمل بالكامل بدون إنترنت! مجموع عملاتي: ${state.coins}"
                            } else {
                                "Try Arcadia — 12 instant offline mini-games! My coins: ${state.coins}"
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    intent,
                                    if (lang == AppLanguage.AR) "شارك أركاديا" else "Share Arcadia"
                                )
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("share_app_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = palette.accent
                        )
                        Text(
                            text = if (lang == AppLanguage.AR) "شارك التطبيق" else "Share App",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x22FF4D4D))
                        .border(1.dp, Color(0x55FF4D4D), RoundedCornerShape(14.dp))
                        .clickable { showResetConfirm = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("reset_data_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = Color(0xFFFF6B6B)
                    )
                    Text(
                        text = if (lang == AppLanguage.AR) "تصفير البيانات" else "Reset All Data",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFF6B6B)
                    )
                }
            }
        }

        // About App
        item {
            SectionCard(title = if (lang == AppLanguage.AR) "نبذة عن التطبيق" else "About Arcadia") {
                Text(
                    text = if (lang == AppLanguage.AR) {
                        "أركاديا (Arcadia) v1.0 — صندوق ألعاب صغيرة يعمل 100% أوفلاين بدون تسجيل دخول أو خوادم خارجية. جميع نقاطك وإنجازاتك وثيماتك محفوظة محلياً على جهازك."
                    } else {
                        "Arcadia v1.0 — A 100% offline mini-game arcade box with zero sign-in or external servers. All scores, badges, and themes are saved locally on your device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalArcadiaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary
        )
        content()
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val palette = LocalArcadiaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = palette.accent)
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent
            )
        )
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val palette = LocalArcadiaPalette.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.accent else palette.surfaceAlt)
            .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else palette.textSecondary,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
        )
    }
}
