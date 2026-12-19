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
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.model.Round
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.ParchmentCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.RubberStamp
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.CreamText
import com.example.ui.theme.RecipeInk
import com.example.ui.theme.RecipeInkMuted
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.StampGold
import com.example.ui.theme.WarmMuted

@Composable
fun BaseScreen(
    round: Round,
    totalRounds: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onStartCooking: () -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val difficultyLabel = when (round.constraint.difficulty) {
        1 -> "ساده"
        2 -> "متوسط"
        else -> "سخت"
    }

    ScreenScaffold(
        title = "شایعهٔ اصلی",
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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "این شایعه، آغاز داستان این دور است.",
                style = MaterialTheme.typography.titleMedium,
                color = SaffronAmber,
            )
            Spacer(modifier = Modifier.height(16.dp))

            ParchmentCard(
                rotationDegrees = -1f,
                showRuledLines = true,
                padding = 26.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    RubberStamp(
                        text = "شایعهٔ دورِ ${FaUtils.toFaNumber(round.index)}",
                        color = StampGold,
                        rotationDegrees = 3f,
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "«${round.baseRumor}»",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RecipeInk,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "کد بذر: ${FaUtils.toFaNumber(kotlin.math.abs(round.seed % 99999L))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RecipeInkMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            DarkKitchenCard(borderColor = BurntCopper.copy(alpha = 0.7f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = SaffronContainer,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = "قانون اجباری",
                            tint = SaffronAmber,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "قانونِ جملهٔ این دور (سطح: $difficultyLabel)",
                            style = MaterialTheme.typography.labelMedium,
                            color = BurntCopper,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = round.constraint.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CreamText,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = round.constraint.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMuted,
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryKitchenButton(
                text = "شروع نوشتن جمله‌ها",
                icon = Icons.Rounded.LocalFireDepartment,
                onClick = onStartCooking,
                testTag = "start_cooking_button",
            )
        }
    }
}
