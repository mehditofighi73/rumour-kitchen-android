package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.lib.Titles
import com.example.model.GameState
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.RecipeInk
import com.example.ui.theme.RecipeInkMuted
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.StampGold
import com.example.ui.theme.WarmMuted

@Composable
fun ScoreboardScreen(
    state: GameState,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRestartGame: () -> Unit,
) {
    BackHandler { onRestartGame() }

    val ranked = remember(state.players) {
        state.players.sortedByDescending { it.score }
    }
    val champion = ranked.firstOrNull()

    ScreenScaffold(
        title = "کارنامهٔ کل بازی",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenHelp = onOpenHelp,
        onRequestHomeOrReset = onRestartGame,
        showResetIcon = true,
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (champion != null) {
                    val champTitle = champion.titles.firstOrNull() ?: Titles.titleForRank(0, champion.score)
                    ParchmentCard(rotationDegrees = -1f, padding = 24.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "قهرمان",
                                tint = StampGold,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            RubberStamp(
                                text = champTitle,
                                color = StampGold,
                                rotationDegrees = 2f,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = champion.name,
                                style = MaterialTheme.typography.displayMedium,
                                color = RecipeInk,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "قهرمان آشپزخانه با ${FaUtils.toFaNumber(champion.score)} امتیاز",
                                style = MaterialTheme.typography.bodyLarge,
                                color = RecipeInkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                Text(
                    text = "رده‌بندی نهایی (${FaUtils.toFaNumber(state.history.size)} دور)",
                    style = MaterialTheme.typography.titleMedium,
                    color = SaffronAmber,
                )

                ranked.forEachIndexed { idx, player ->
                    val title = player.titles.firstOrNull() ?: Titles.titleForRank(idx, player.score)
                    val borderColor = when (idx) {
                        0 -> SaffronAmber
                        1 -> BurntCopper
                        2 -> HerbMint
                        else -> MaterialTheme.colorScheme.outline
                    }
                    DarkKitchenCard(borderColor = borderColor, padding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    color = if (idx == 0) SaffronContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(
                                        text = "#${FaUtils.toFaNumber(idx + 1)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (idx == 0) SaffronAmber else CreamText,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = player.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CreamText,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SaffronAmber,
                                    )
                                }
                            }
                            Text(
                                text = "${FaUtils.toFaNumber(player.score)} امتیاز",
                                style = MaterialTheme.typography.titleMedium,
                                color = CreamText,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                if (state.history.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "دفترچهٔ منوهای پخته‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmMuted,
                    )
                    state.history.forEach { r ->
                        DarkKitchenCard(padding = 12.dp) {
                            Text(
                                text = "دور ${FaUtils.toFaNumber(r.index)}: ${r.menu.dishName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronAmber,
                            )
                            Text(
                                text = r.menu.price,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMuted,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                PrimaryKitchenButton(
                    text = "شروع دوباره",
                    icon = Icons.Rounded.Refresh,
                    onClick = onRestartGame,
                    testTag = "scoreboard_restart_button",
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            ConfettiOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}
