package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lib.FaUtils
import com.example.ui.components.DarkKitchenCard
import com.example.ui.components.PrimaryKitchenButton
import com.example.ui.components.ScreenScaffold
import com.example.ui.theme.CreamText
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SmokeBorder
import com.example.ui.theme.WalnutSurface
import com.example.ui.theme.WarmMuted

@Composable
fun SetupScreen(
    playerCount: Int,
    names: List<String>,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBackHome: () -> Unit,
    onOpenHelp: () -> Unit,
    onCountChange: (Int) -> Unit,
    onNameChange: (Int, String) -> Unit,
    onShuffleNames: () -> Unit,
    onConfirm: () -> Unit,
) {
    BackHandler { onBackHome() }

    ScreenScaffold(
        title = "چیدمانِ سرآشپزها",
        soundEnabled = soundEnabled,
        onToggleSound = onToggleSound,
        onOpenHelp = onOpenHelp,
        onRequestHomeOrReset = onBackHome,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            DarkKitchenCard(borderColor = SaffronAmber.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تعداد بازیکن‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            color = CreamText,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "از ۳ تا ۱۲ نفر دور هم",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMuted,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = WalnutSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SmokeBorder),
                        ) {
                            IconButton(
                                onClick = { onCountChange(playerCount - 1) },
                                enabled = playerCount > 3,
                                modifier = Modifier.testTag("player_count_minus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "کم کردن تعداد بازیکن",
                                    tint = if (playerCount > 3) SaffronAmber else WarmMuted.copy(alpha = 0.35f),
                                )
                            }
                        }

                        Text(
                            text = FaUtils.toFaNumber(playerCount),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SaffronAmber,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )

                        Surface(
                            color = WalnutSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SmokeBorder),
                        ) {
                            IconButton(
                                onClick = { onCountChange(playerCount + 1) },
                                enabled = playerCount < 12,
                                modifier = Modifier.testTag("player_count_plus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "زیاد کردن تعداد بازیکن",
                                    tint = if (playerCount < 12) SaffronAmber else WarmMuted.copy(alpha = 0.35f),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "نام سرآشپزها",
                    style = MaterialTheme.typography.titleMedium,
                    color = CreamText,
                )
                TextButton(
                    onClick = onShuffleNames,
                    modifier = Modifier.testTag("shuffle_names_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = SaffronAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "نام‌های خنده‌دار جدید", color = SaffronAmber)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(names) { index, name ->
                    OutlinedTextField(
                        value = name,
                        onValueChange = { onNameChange(index, it.take(26)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_name_input_$index"),
                        label = { Text("سرآشپز ${FaUtils.toFaNumber(index + 1)}") },
                        leadingIcon = {
                            Surface(
                                color = SaffronContainer,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = FaUtils.toFaNumber(index + 1),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SaffronAmber,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SaffronAmber,
                            unfocusedBorderColor = SmokeBorder,
                            focusedTextColor = CreamText,
                            unfocusedTextColor = CreamText,
                            focusedContainerColor = WalnutSurface.copy(alpha = 0.7f),
                            unfocusedContainerColor = WalnutSurface.copy(alpha = 0.4f),
                            focusedLabelColor = SaffronAmber,
                            unfocusedLabelColor = WarmMuted,
                            cursorColor = SaffronAmber,
                        ),
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryKitchenButton(
                text = "سرو کن!",
                icon = Icons.Rounded.Restaurant,
                onClick = onConfirm,
                modifier = Modifier.padding(bottom = 18.dp),
                testTag = "confirm_setup_button",
            )
        }
    }
}
