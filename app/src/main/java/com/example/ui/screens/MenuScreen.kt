package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.lib.FaUtils
import com.example.lib.MenuExport
import com.example.model.GameState
import com.example.model.Round
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.ScreenScaffold
import com.example.ui.components.SecondaryKitchenButton
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.RecipeInk
import com.example.ui.theme.RecipeInkMuted
import com.example.ui.theme.RecipeLine
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.StampCrimson
import com.example.ui.theme.StampGold
import com.example.ui.theme.StampGreen

@Composable
fun MenuScreen(
    state: GameState,
    round: Round,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onNextRound: () -> Unit,
    onFinishScoreboard: () -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val context = LocalContext.current
    val playersById = remember(state.players) { state.players.associateBy { it.id } }
    val saboteurName = playersById[round.secretSaboteurId]?.name ?: "نامشخص"
    val bestWinner = round.ingredients.maxByOrNull { it.votes.best.size }
    val isLastRound = round.index >= state.totalRounds

    ScreenScaffold(
        title = "منوی امشب",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenHelp = onOpenHelp,
        onRequestHomeOrReset = onRequestHomeOrReset,
        roundBadge = round.index,
        totalRounds = state.totalRounds,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ParchmentCard(showRuledLines = true, padding = 24.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    RubberStamp(
                        text = "منوی رسمی آشپزخانه",
                        color = StampGold,
                        rotationDegrees = -2f,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = round.menu.dishName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = StampCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = round.menu.price,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RecipeInkMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تاریخ سرو: ${round.menu.servedAtPersian}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RecipeInkMuted,
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = RecipeLine, thickness = 1.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "شایعهٔ کامل:",
                        style = MaterialTheme.typography.labelLarge,
                        color = StampGold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = round.baseRumor,
                        style = MaterialTheme.typography.bodyLarge,
                        color = RecipeInk,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "جمله‌هایی که به شایعه اضافه شد:",
                        style = MaterialTheme.typography.labelLarge,
                        color = StampGold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    round.ingredients.forEachIndexed { idx, ing ->
                        val author = playersById[ing.authorId]?.name ?: "سرآشپز"
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${FaUtils.toFaNumber(idx + 1)}. $author",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (ing.isLie) StampCrimson else StampGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (ing.isLie) {
                                    Text(
                                        text = "دروغِ خرابکار",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StampCrimson,
                                    )
                                }
                            }
                            Text(
                                text = ing.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RecipeInk,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = RecipeLine, thickness = 1.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "سرآشپزها: " + state.players.joinToString("، ") { it.name },
                        style = MaterialTheme.typography.bodySmall,
                        color = RecipeInkMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "خرابکارِ دور: $saboteurName" +
                            if (bestWinner != null && bestWinner.votes.best.isNotEmpty()) {
                                "  •  بهترین جمله: ${playersById[bestWinner.authorId]?.name.orEmpty()}"
                            } else {
                                ""
                            },
                        style = MaterialTheme.typography.labelMedium,
                        color = StampGreen,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            SecondaryKitchenButton(
                text = "دانلود تصویر منو",
                icon = Icons.Rounded.Download,
                borderColor = SaffronAmber,
                contentColor = SaffronAmber,
                onClick = {
                    val result = MenuExport.saveAndShareMenuPng(context, state, round)
                    val msg = if (result.isSuccess) {
                        context.getString(R.string.menu_saved_success)
                    } else {
                        context.getString(R.string.menu_save_error)
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                testTag = "download_menu_png_button",
            )

            SecondaryKitchenButton(
                text = "کپی متن برای گروه",
                icon = Icons.Rounded.ContentCopy,
                onClick = {
                    MenuExport.copyMenuText(context, state, round)
                    Toast.makeText(context, context.getString(R.string.menu_copied), Toast.LENGTH_SHORT).show()
                },
                testTag = "copy_menu_text_button",
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (!isLastRound) {
                PrimaryKitchenButton(
                    text = "دور بعدی (شایعهٔ تازه)",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onNextRound,
                    testTag = "next_round_button",
                )
                SecondaryKitchenButton(
                    text = "پایان و کارنامه",
                    icon = Icons.Rounded.EmojiEvents,
                    borderColor = BurntCopper,
                    contentColor = BurntCopper,
                    onClick = onFinishScoreboard,
                    testTag = "finish_scoreboard_button",
                )
            } else {
                PrimaryKitchenButton(
                    text = "پایان و کارنامه",
                    icon = Icons.Rounded.EmojiEvents,
                    onClick = onFinishScoreboard,
                    testTag = "finish_scoreboard_button",
                )
                SecondaryKitchenButton(
                    text = "یک دورِ اضافه بپزیم!",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onNextRound,
                    testTag = "next_round_button",
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
