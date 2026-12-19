package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.model.Player
import com.example.model.Round
import com.example.model.VotePhase
import com.example.store.GameReducer
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.ChiliError
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SmokeBorder
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.WarmMuted

@Composable
fun VoteScreen(
    round: Round,
    players: List<Player>,
    totalRounds: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onSelectVoter: (Int) -> Unit,
    onCastVote: (voterId: String, ingredientId: String, phase: VotePhase) -> Unit,
    onAdvancePhase: () -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val playersById = remember(players) { players.associateBy { it.id } }
    val currentVoter = players.getOrNull(round.currentVoterIndex) ?: players.firstOrNull() ?: return
    val phase = round.votePhase
    val phaseIndex = when (phase) {
        VotePhase.BELIEVED -> 1
        VotePhase.LIE -> 2
        VotePhase.BEST -> 3
    }
    val votedCount = GameReducer.countVotersInPhase(round.ingredients, phase)
    val allVoted = players.all { GameReducer.hasVotedInPhase(round.ingredients, it.id, phase) }
    val remainingVoters = players.count { !GameReducer.hasVotedInPhase(round.ingredients, it.id, phase) }
    val accentColor = when (phase) {
        VotePhase.BELIEVED -> HerbMint
        VotePhase.LIE -> ChiliError
        VotePhase.BEST -> SaffronAmber
    }

    ScreenScaffold(
        title = "انتخاب‌گری",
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Phase progress header
            DarkKitchenCard(borderColor = accentColor.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "مرحلهٔ ${FaUtils.toFaNumber(phaseIndex)} از ۳",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                    )
                    Text(
                        text = "${FaUtils.toFaNumber(votedCount)} از ${FaUtils.toFaNumber(players.size)} نفر رأی دادند",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMuted,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = phase.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = CreamText,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = phase.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { votedCount.toFloat() / players.size.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = accentColor,
                    trackColor = WalnutSurface,
                )
            }

            // Voter selector strip
            Text(
                text = "نوبت رأی با کیست؟ برای انتخاب بازیکن دیگر، نامش را بزن:",
                style = MaterialTheme.typography.labelMedium,
                color = WarmMuted,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                players.forEachIndexed { idx, p ->
                    val isCurrent = idx == round.currentVoterIndex
                    val hasVoted = GameReducer.hasVotedInPhase(round.ingredients, p.id, phase)
                    Surface(
                        color = when {
                            isCurrent -> SaffronContainer
                            hasVoted -> WalnutSurface.copy(alpha = 0.85f)
                            else -> WalnutSurface.copy(alpha = 0.4f)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isCurrent) 1.8.dp else 1.dp,
                            color = when {
                                isCurrent -> accentColor
                                hasVoted -> HerbMint.copy(alpha = 0.6f)
                                else -> SmokeBorder
                            },
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onSelectVoter(idx) }
                            .testTag("voter_chip_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (hasVoted) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "رأی داده",
                                    tint = HerbMint,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCurrent) CreamText else WarmMuted,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Ingredient cards to vote on
            Text(
                text = "«${currentVoter.name}»، یکی از جمله‌های زیر را انتخاب کن:",
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
            )

            round.ingredients.forEachIndexed { idx, ing ->
                val authorName = playersById[ing.authorId]?.name ?: "سرآشپز"
                val isOwn = ing.authorId == currentVoter.id
                val voteList = when (phase) {
                    VotePhase.BELIEVED -> ing.votes.believed
                    VotePhase.LIE -> ing.votes.lieGuessed
                    VotePhase.BEST -> ing.votes.best
                }
                val selectedByCurrent = currentVoter.id in voteList

                Surface(
                    color = when {
                        selectedByCurrent -> accentColor.copy(alpha = 0.16f)
                        isOwn -> WalnutSurface.copy(alpha = 0.35f)
                        else -> WalnutSurface.copy(alpha = 0.78f)
                    },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (selectedByCurrent) 2.dp else 1.2.dp,
                        color = if (selectedByCurrent) accentColor else SmokeBorder,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .clickable(enabled = !isOwn) {
                            onCastVote(currentVoter.id, ing.id, phase)
                        }
                        .testTag("vote_card_$idx"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = authorName,
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronAmber,
                            )
                            Surface(
                                color = if (voteList.isNotEmpty()) accentColor.copy(alpha = 0.22f) else SmokeBorder.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = when (phase) {
                                            VotePhase.BEST -> Icons.Rounded.Star
                                            VotePhase.LIE -> Icons.Rounded.Visibility
                                            VotePhase.BELIEVED -> Icons.Rounded.HowToVote
                                        },
                                        contentDescription = null,
                                        tint = if (voteList.isNotEmpty()) accentColor else WarmMuted,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "${FaUtils.toFaNumber(voteList.size)} رأی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CreamText,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ing.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isOwn) WarmMuted.copy(alpha = 0.65f) else CreamText,
                        )

                        if (isOwn) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "این جمله را خودت نوشته‌ای؛ نمی‌توانی به آن رأی بدهی.",
                                style = MaterialTheme.typography.labelSmall,
                                color = BurntCopper,
                            )
                        } else if (selectedByCurrent) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "انتخابِ فعلیِ ${currentVoter.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val nextLabel = when (phase) {
                VotePhase.BELIEVED -> "مرحلهٔ بعد: جملهٔ ساختگی"
                VotePhase.LIE -> "مرحلهٔ بعد: بهترین جمله"
                VotePhase.BEST -> "نمایش نتیجه و نقش مخفی"
            }
            PrimaryKitchenButton(
                text = if (allVoted) nextLabel else "هنوز ${FaUtils.toFaNumber(remainingVoters)} نفر باید رأی بدهند",
                icon = Icons.Rounded.HowToVote,
                enabled = allVoted,
                onClick = onAdvancePhase,
                containerColor = if (phase == VotePhase.BEST) BurntCopper else SaffronAmber,
                testTag = "advance_vote_button",
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
