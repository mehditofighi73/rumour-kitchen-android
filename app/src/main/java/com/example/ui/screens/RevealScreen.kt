package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.RolesData
import com.example.lib.FaUtils
import com.example.model.Player
import com.example.model.Round
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.ChiliError
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.RecipeInk
import com.example.ui.theme.RecipeInkMuted
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.StampCrimson
import com.example.ui.theme.StampGold
import com.example.ui.theme.StampGreen
import com.example.ui.theme.StampIndigo
import com.example.ui.theme.WarmMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RevealScreen(
    round: Round,
    players: List<Player>,
    totalRounds: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onGoToMenu: () -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val playersById = remember(players) { players.associateBy { it.id } }
    val saboteurName = playersById[round.secretSaboteurId]?.name ?: "نامشخص"
    val maxBestVotes = round.ingredients.maxOfOrNull { it.votes.best.size } ?: 0
    val maxBelievedVotes = round.ingredients.maxOfOrNull { it.votes.believed.size } ?: 0

    var visible by remember(round.index) { mutableStateOf(false) }
    LaunchedEffect(round.index) { visible = true }

    ScreenScaffold(
        title = "افشای نتایجِ دور ${FaUtils.toFaNumber(round.index)}",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenHelp = onOpenHelp,
        onRequestHomeOrReset = onRequestHomeOrReset,
        roundBadge = round.index,
        totalRounds = totalRounds,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Saboteur reveal card
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                ) {
                    ParchmentCard(rotationDegrees = -1f, padding = 20.dp) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            RubberStamp(
                                text = if (round.saboteurCaught) "دروغ لو رفت!" else "دروغِ بی‌نقص!",
                                color = if (round.saboteurCaught) StampCrimson else StampGreen,
                                rotationDegrees = -4f,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "خرابکار این دور",
                                style = MaterialTheme.typography.labelLarge,
                                color = RecipeInkMuted,
                            )
                            Text(
                                text = saboteurName,
                                style = MaterialTheme.typography.displayMedium,
                                color = RecipeInk,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (round.saboteurCaught) {
                                    "جملهٔ ساختگی پیدا شد؛ هرکس درست حدس زد ۱ امتیاز گرفت و خرابکار ۱ امتیاز از دست داد."
                                } else {
                                    "کسی جملهٔ ساختگی را پیدا نکرد؛ خرابکار ۲ امتیاز اضافه گرفت."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = RecipeInkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Ingredient cards with winner stamps
                Text(
                    text = "جمله‌های این دور",
                    style = MaterialTheme.typography.titleMedium,
                    color = SaffronAmber,
                )

                round.ingredients.forEach { ing ->
                    val authorName = playersById[ing.authorId]?.name ?: "سرآشپز"
                    val isBest = maxBestVotes > 0 && ing.votes.best.size == maxBestVotes
                    val isBelieved = maxBelievedVotes > 0 && ing.votes.believed.size == maxBelievedVotes
                    val isFastest = ing.authorId == round.fastestPlayerId

                    ParchmentCard(padding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = authorName,
                                style = MaterialTheme.typography.titleMedium,
                                color = RecipeInk,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "باورپذیر: ${FaUtils.toFaNumber(ing.votes.believed.size)} | ساختگی: ${FaUtils.toFaNumber(ing.votes.lieGuessed.size)} | بهترین: ${FaUtils.toFaNumber(ing.votes.best.size)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RecipeInkMuted,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ing.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RecipeInk,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isBest) RubberStamp(text = "بهترین جمله", color = StampGold, rotationDegrees = -2f)
                            if (isBelieved) RubberStamp(text = "باورپذیرترین", color = StampGreen, rotationDegrees = 2f)
                            if (ing.isLie) {
                                RubberStamp(
                                    text = if (round.saboteurCaught) "ساختگی؛ پیدا شد" else "ساختگی؛ پیدا نشد",
                                    color = StampCrimson,
                                    rotationDegrees = -3f,
                                )
                            }
                            if (isFastest) RubberStamp(text = "سریع‌ترین دست", color = StampIndigo, rotationDegrees = 1f)
                        }
                    }
                }

                // Animated round score deltas
                Text(
                    text = "امتیازهای این دور",
                    style = MaterialTheme.typography.titleMedium,
                    color = CreamText,
                )

                round.scoreDeltas.sortedByDescending { it.total }.forEach { delta ->
                    val name = playersById[delta.playerId]?.name ?: "سرآشپز"
                    val totalScore = playersById[delta.playerId]?.score ?: 0
                    DarkKitchenCard(
                        borderColor = if (delta.total > 0) HerbMint.copy(alpha = 0.55f) else BurntCopper.copy(alpha = 0.45f),
                        padding = 14.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CreamText,
                                    fontWeight = FontWeight.Bold,
                                )
                                val details = buildList {
                                    if (delta.believedPoints > 0) add("باور +${FaUtils.toFaNumber(delta.believedPoints)}")
                                    if (delta.lieCatchPoints > 0) add("کشف دروغ +${FaUtils.toFaNumber(delta.lieCatchPoints)}")
                                    if (delta.bestPoints > 0) add("بهترین +${FaUtils.toFaNumber(delta.bestPoints)}")
                                    if (delta.saboteurBonusOrPenalty > 0) add("فرار خرابکار +${FaUtils.toFaNumber(delta.saboteurBonusOrPenalty)}")
                                    if (delta.saboteurBonusOrPenalty < 0) add("لو رفتن ${FaUtils.toFaNumber(delta.saboteurBonusOrPenalty)}")
                                    if (delta.speedBonus > 0) add("سرعت +${FaUtils.toFaNumber(delta.speedBonus)}")
                                }.joinToString(" • ").ifEmpty { "بدون تغییر امتیاز" }
                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMuted,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val sign = if (delta.total >= 0) "+" else ""
                                Text(
                                    text = "$sign${FaUtils.toFaNumber(delta.total)}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = when {
                                        delta.total > 0 -> HerbMint
                                        delta.total < 0 -> ChiliError
                                        else -> WarmMuted
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "مجموع: ${FaUtils.toFaNumber(totalScore)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SaffronAmber,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                PrimaryKitchenButton(
                    text = "منو را ببین",
                    icon = Icons.Rounded.RestaurantMenu,
                    onClick = onGoToMenu,
                    testTag = "go_to_menu_button",
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            // Carnival confetti overlay
            ConfettiOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}
