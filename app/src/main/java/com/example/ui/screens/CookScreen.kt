package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.lib.Validator
import com.example.model.Player
import com.example.model.Round
import com.example.ui.components.CircularCookTimer
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.BurntCopper
import com.example.ui.theme.ChiliError
import com.example.ui.theme.ChiliErrorBg
import com.example.ui.theme.CreamText
import com.example.ui.theme.HerbMint
import com.example.ui.theme.HerbMintBg
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SmokeBorder
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.WarmMuted
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CookScreen(
    round: Round,
    players: List<Player>,
    totalRounds: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    onRequestHomeOrReset: () -> Unit,
    onTickSound: (urgent: Boolean) -> Unit,
    onSubmitIngredient: (text: String, responseMs: Long) -> Unit,
) {
    BackHandler { onRequestHomeOrReset() }

    val currentPlayer = players.getOrNull(round.cookIndex) ?: return
    val playersById = remember(players) { players.associateBy { it.id } }
    val totalSeconds = 90

    var text by remember(round.index, round.cookIndex) { mutableStateOf("") }
    var secondsLeft by remember(round.index, round.cookIndex) { mutableIntStateOf(totalSeconds) }
    var turnStartMs by remember(round.index, round.cookIndex) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(round.index, round.cookIndex) {
        secondsLeft = totalSeconds
        turnStartMs = System.currentTimeMillis()
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft in 1..10) {
                onTickSound(secondsLeft <= 5)
            }
        }
    }

    val validation by remember(text, round.constraint) {
        derivedStateOf { Validator.validate(text, round.constraint) }
    }
    val barColor by animateColorAsState(
        targetValue = when {
            text.isBlank() -> WalnutSurface
            validation.isValid -> HerbMintBg
            else -> ChiliErrorBg
        },
        label = "validation_bg",
    )
    val barBorder by animateColorAsState(
        targetValue = when {
            text.isBlank() -> SmokeBorder
            validation.isValid -> HerbMint
            else -> ChiliError
        },
        label = "validation_border",
    )

    ScreenScaffold(
        title = "نوبتِ پخت",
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
            // Turn header with circular timer
            DarkKitchenCard(borderColor = SaffronAmber.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نوبتِ ${FaUtils.toFaNumber(round.cookIndex + 1)} از ${FaUtils.toFaNumber(players.size)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SaffronAmber,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentPlayer.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CreamText,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (secondsLeft == 0) "زمان تمام شد؛ جمله‌ات را ثبت کن." else "طبق نقشت، یک جمله به شایعه اضافه کن.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (secondsLeft <= 10) ChiliError else WarmMuted,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    CircularCookTimer(secondsRemaining = secondsLeft, totalSeconds = totalSeconds)
                }
            }

            // Compact base rumor + constraint reminder
            DarkKitchenCard(
                containerColor = WalnutSurface.copy(alpha = 0.7f),
                borderColor = BurntCopper.copy(alpha = 0.5f),
                padding = 12.dp,
            ) {
                Text(
                    text = "شایعهٔ اصلی: ${round.baseRumor}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CreamText,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = BurntCopper,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "قانون جمله: ${round.constraint.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SaffronAmber,
                    )
                }
            }

            // Previously added ingredients in order
            if (round.ingredients.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "جمله‌هایی که تا این لحظه نوشته شده (${FaUtils.toFaNumber(round.ingredients.size)})",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmMuted,
                    )
                    round.ingredients.forEachIndexed { idx, ing ->
                        val authorName = playersById[ing.authorId]?.name ?: "سرآشپز"
                        Surface(
                            color = WalnutSurface.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SmokeBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = "${FaUtils.toFaNumber(idx + 1)}.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SaffronAmber,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                                Column {
                                    Text(
                                        text = authorName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmMuted,
                                    )
                                    Text(
                                        text = ing.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CreamText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Text input + word/char counter
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(150) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ingredient_input"),
                minLines = 3,
                maxLines = 5,
                label = { Text("جملهٔ تو برای ادامهٔ داستان") },
                placeholder = { Text(round.constraint.hint) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronAmber,
                    unfocusedBorderColor = SmokeBorder,
                    focusedTextColor = CreamText,
                    unfocusedTextColor = CreamText,
                    focusedContainerColor = WalnutSurface.copy(alpha = 0.85f),
                    unfocusedContainerColor = WalnutSurface.copy(alpha = 0.5f),
                    focusedLabelColor = SaffronAmber,
                    unfocusedLabelColor = WarmMuted,
                    cursorColor = SaffronAmber,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${FaUtils.toFaNumber(validation.wordCount)} کلمه",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMuted,
                )
                Text(
                    text = "${FaUtils.toFaNumber(validation.charCount)} از ۱۴۰ حرف",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (validation.charCount > 140) ChiliError else WarmMuted,
                )
            }

            // Live green/red constraint validation bar
            Surface(
                color = barColor,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, barBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("validation_bar"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (validation.isValid) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = when {
                            text.isBlank() -> WarmMuted
                            validation.isValid -> HerbMint
                            else -> ChiliError
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = validation.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CreamText,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            // 6 quick-pick suggested spices (editable)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SaffronAmber,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "پیشنهاد جمله (قابل ویرایش):",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmMuted,
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    round.suggestedSpices.forEachIndexed { idx, spice ->
                        Surface(
                            color = SaffronContainer.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SaffronAmber.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clickable { text = spice }
                                .testTag("suggested_spice_$idx"),
                        ) {
                            Text(
                                text = spice,
                                style = MaterialTheme.typography.bodySmall,
                                color = CreamText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PrimaryKitchenButton(
                text = "ثبت جمله",
                icon = Icons.Rounded.Restaurant,
                enabled = validation.isValid,
                onClick = {
                    val elapsed = (System.currentTimeMillis() - turnStartMs).coerceAtLeast(1L)
                    onSubmitIngredient(text, elapsed)
                },
                testTag = "submit_ingredient_button",
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
