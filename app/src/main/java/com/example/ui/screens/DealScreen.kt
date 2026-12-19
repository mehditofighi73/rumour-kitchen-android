package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.RolesData
import com.example.lib.FaUtils
import com.example.model.Player
import com.example.model.Round
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.ChiliError
import com.example.ui.theme.ChiliErrorBg
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.RecipeInk
import com.example.ui.theme.RecipeInkMuted
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.StampCrimson
import com.example.ui.theme.StampGreen
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.WarmMuted
import kotlinx.coroutines.delay

@Composable
fun DealScreen(
    round: Round,
    players: List<Player>,
    totalRounds: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onRevealRole: () -> Unit,
    onHideAndNext: () -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val currentPlayer = players.getOrNull(round.dealIndex) ?: return
    val isSaboteur = currentPlayer.id == round.secretSaboteurId
    val isWitness = currentPlayer.id == round.secretWitnessId

    // Strict 3-second auto-hide countdown when role is revealed
    var secondsLeft by remember(round.dealIndex, round.dealRoleVisible) { mutableIntStateOf(3) }
    LaunchedEffect(round.dealIndex, round.dealRoleVisible) {
        if (round.dealRoleVisible) {
            secondsLeft = 3
            while (secondsLeft > 0) {
                delay(1000L)
                secondsLeft--
            }
            onHideAndNext()
        }
    }

    ScreenScaffold(
        title = "پخشِ نقش‌ها",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenHelp = onOpenHelp,
        onRequestHomeOrReset = onRequestHomeOrReset,
        roundBadge = round.index,
        totalRounds = totalRounds,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "نفر ${FaUtils.toFaNumber(round.dealIndex + 1)} از ${FaUtils.toFaNumber(players.size)}",
                style = MaterialTheme.typography.labelLarge,
                color = SaffronAmber,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (round.dealIndex + 1).toFloat() / players.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = SaffronAmber,
                trackColor = WalnutSurface,
            )

            Spacer(modifier = Modifier.height(26.dp))

            AnimatedContent(
                targetState = round.dealRoleVisible,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut() },
                label = "role_card_flip",
            ) { visible ->
                if (!visible) {
                    DarkKitchenCard(
                        borderColor = SaffronAmber.copy(alpha = 0.6f),
                        padding = 26.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "کارت مخفی",
                                tint = SaffronAmber,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "نوبتِ نفر بعدی:",
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmMuted,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentPlayer.name,
                                style = MaterialTheme.typography.displayMedium,
                                color = CreamText,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                color = ChiliErrorBg,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = ChiliError,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "دیگران نگاه نکنند! گوشی را بدهید به ${currentPlayer.name}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CreamText,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(22.dp))
                            PrimaryKitchenButton(
                                text = "نگاه کن (۳ ثانیه)",
                                icon = Icons.Rounded.Visibility,
                                onClick = onRevealRole,
                                testTag = "reveal_role_button",
                            )
                        }
                    }
                } else {
                    ParchmentCard(
                        rotationDegrees = if (isSaboteur) -1.5f else 1f,
                        padding = 24.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "کارتِ مخفیِ ${currentPlayer.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RecipeInkMuted,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            RubberStamp(
                                text = when {
                                    isSaboteur -> RolesData.SABOTEUR_TITLE
                                    isWitness -> RolesData.WITNESS_TITLE
                                    else -> "سرآشپزِ عادی"
                                },
                                color = if (isSaboteur) StampCrimson else StampGreen,
                                rotationDegrees = -3f,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = when {
                                    isSaboteur -> RolesData.SABOTEUR_DESC
                                    isWitness -> RolesData.WITNESS_DESC
                                    else -> "یک جزئیِ باورپذیر و دقیق به شایعه اضافه کن تا دروغِ خرابکار بهتر به چشم بیاید و تو رأی «باور کردم» یا «بهترین ادویه» بگیری."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = RecipeInk,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "پنهان‌شدن خودکار تا ${FaUtils.toFaNumber(secondsLeft)} ثانیه...",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSaboteur) StampCrimson else StampGreen,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PrimaryKitchenButton(
                                text = if (round.dealIndex + 1 >= players.size) "پنهان کن و برو به شایعه" else "پنهان کن و بده به نفر بعد",
                                icon = Icons.Rounded.VisibilityOff,
                                onClick = onHideAndNext,
                                containerColor = if (isSaboteur) BurntCopper else HerbMint,
                                testTag = "hide_role_button",
                            )
                        }
                    }
                }
            }
        }
    }
}
